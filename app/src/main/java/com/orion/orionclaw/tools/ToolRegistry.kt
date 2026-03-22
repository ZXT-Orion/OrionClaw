package com.orion.orionclaw.tools

import com.orion.orionclaw.ai.LLMProvider

/**
 * Registry of all available tools.
 * Tools register themselves here; AgentLoop queries this for tool definitions.
 * Provided via AppModule with all tools pre-registered.
 */
class ToolRegistry {

    private val tools = mutableMapOf<String, Tool>()

    fun register(tool: Tool) {
        tools[tool.name] = tool
    }

    fun get(name: String): Tool? = tools[name]

    fun getAll(): List<Tool> = tools.values.toList()

    /**
     * Convert all registered tools to LLMProvider.ToolDefinition format
     * for inclusion in API calls.
     */
    fun toToolDefinitions(): List<LLMProvider.ToolDefinition> {
        return tools.values.map { tool ->
            LLMProvider.ToolDefinition(
                name = tool.name,
                description = tool.description,
                parameters = tool.parameters
            )
        }
    }
}
