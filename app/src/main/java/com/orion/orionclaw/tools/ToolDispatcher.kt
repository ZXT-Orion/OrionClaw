package com.orion.orionclaw.tools

import com.google.gson.JsonObject
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.security.PermissionGate
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatches tool calls with permission checking and timeout.
 */
@Singleton
class ToolDispatcher @Inject constructor(
    private val registry: ToolRegistry,
    private val permissionGate: PermissionGate
) {
    companion object {
        private const val TOOL_TIMEOUT_MS = 30_000L
    }

    /**
     * Execute a tool call with security checks.
     */
    suspend fun dispatch(toolName: String, args: JsonObject): ToolResult {
        // Kill Switch check
        if (KillSwitch.isActive.value) {
            return ToolResult("Operation blocked: Kill Switch is active", isError = true)
        }

        val tool = registry.get(toolName)
            ?: return ToolResult("Unknown tool: $toolName", isError = true)

        // Permission check for device operations
        if (tool.requiresDevicePermission) {
            val allowed = permissionGate.checkDeviceOperation(
                toolName = toolName,
                description = "Execute $toolName with args: ${args.toString().take(200)}"
            )
            if (!allowed) {
                return ToolResult("Operation denied by user", isError = true)
            }
        }

        // Execute with timeout
        return withTimeoutOrNull(TOOL_TIMEOUT_MS) {
            try {
                tool.execute(args)
            } catch (e: Exception) {
                ToolResult("Tool execution error: ${e.message}", isError = true)
            }
        } ?: ToolResult("Tool execution timed out after ${TOOL_TIMEOUT_MS}ms", isError = true)
    }
}
