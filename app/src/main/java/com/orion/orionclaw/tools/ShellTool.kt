package com.orion.orionclaw.tools

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Restricted shell command execution tool.
 * Only allows a whitelist of safe, read-only commands.
 * No root, no destructive operations.
 */
class ShellTool(private val workspaceDir: File?) : Tool {

    companion object {
        /** Commands allowed to execute (read-only / informational only) */
        private val ALLOWED_COMMANDS = setOf(
            "ls", "pwd", "whoami", "id", "date",
            "cat", "head", "tail", "wc",
            "df", "du", "free",
            "ps", "top", "uptime",
            "uname", "getprop",
            "ping", "nslookup", "ifconfig", "ip",
            "dumpsys", "pm", "am", "settings",
            "echo", "printf", "env", "printenv"
        )

        /** Patterns that are always blocked */
        private val BLOCKED_PATTERNS = listOf(
            "rm ", "rm\t", "rmdir",
            "chmod", "chown", "chgrp",
            "kill", "pkill", "killall",
            "reboot", "shutdown", "poweroff",
            "mount", "umount",
            "su ", "su\t", "sudo",
            "dd ", "mkfs", "format",
            "> /", ">> /",       // redirect to root paths
            "| rm", "| su",      // pipe to destructive
            "; rm", "; su",
            "&& rm", "&& su"
        )

        private const val TIMEOUT_SECONDS = 15L
        private const val MAX_OUTPUT_CHARS = 10_000
    }

    override val name = "shell"
    override val description = """Execute a restricted shell command on the device.
Only safe, read-only commands are allowed (ls, cat, ps, df, getprop, pm list, etc.).
Destructive commands (rm, chmod, kill, reboot, su) are blocked.
Timeout: 15 seconds. Output truncated at 10,000 characters."""

    override val parameters: JsonObject
        get() {
            val schema = JsonObject()
            schema.addProperty("type", "object")
            val props = JsonObject()

            val cmdProp = JsonObject()
            cmdProp.addProperty("type", "string")
            cmdProp.addProperty("description", "The shell command to execute")
            props.add("command", cmdProp)

            schema.add("properties", props)
            val required = JsonArray()
            required.add("command")
            schema.add("required", required)
            return schema
        }

    override val requiresDevicePermission: Boolean = true

    override suspend fun execute(args: JsonObject): ToolResult {
        val command = args.get("command")?.asString
            ?: return ToolResult("Missing 'command' parameter", isError = true)

        // Security check
        val validation = validateCommand(command)
        if (validation != null) {
            return ToolResult(validation, isError = true)
        }

        return withContext(Dispatchers.IO) {
            try {
                val process = ProcessBuilder("sh", "-c", command)
                    .apply {
                        // Run in workspace directory if available
                        workspaceDir?.let { directory(it) }
                        redirectErrorStream(true)
                    }
                    .start()

                val completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                val output = process.inputStream.bufferedReader().readText()

                if (!completed) {
                    process.destroyForcibly()
                    return@withContext ToolResult("Command timed out after ${TIMEOUT_SECONDS}s", isError = true)
                }

                val exitCode = process.exitValue()
                val truncated = if (output.length > MAX_OUTPUT_CHARS) {
                    output.take(MAX_OUTPUT_CHARS) + "\n... (truncated)"
                } else {
                    output
                }

                if (exitCode == 0) {
                    ToolResult(truncated.ifEmpty { "(no output)" })
                } else {
                    ToolResult("Exit code $exitCode:\n$truncated", isError = true)
                }
            } catch (e: Exception) {
                ToolResult("Shell error: ${e.message}", isError = true)
            }
        }
    }

    private fun validateCommand(command: String): String? {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return "Empty command"

        // Check blocked patterns
        for (pattern in BLOCKED_PATTERNS) {
            if (trimmed.contains(pattern, ignoreCase = true)) {
                return "Blocked: command contains '$pattern' which is not allowed"
            }
        }

        // Extract the base command (first word)
        val baseCommand = trimmed.split("\\s+".toRegex(), limit = 2).firstOrNull()
            ?.split("/")?.lastOrNull()  // handle /bin/ls etc.
            ?: return "Could not parse command"

        // Check if piped — validate each command in the pipe
        if (trimmed.contains("|")) {
            val parts = trimmed.split("|").map { it.trim() }
            for (part in parts) {
                val partCmd = part.split("\\s+".toRegex(), limit = 2).firstOrNull()
                    ?.split("/")?.lastOrNull() ?: continue
                if (partCmd !in ALLOWED_COMMANDS && partCmd != "grep" && partCmd != "sort"
                    && partCmd != "uniq" && partCmd != "head" && partCmd != "tail"
                    && partCmd != "wc" && partCmd != "awk" && partCmd != "sed"
                    && partCmd != "cut" && partCmd != "tr") {
                    return "Blocked: '$partCmd' is not in the allowed command list"
                }
            }
            return null // All pipe parts are OK
        }

        if (baseCommand !in ALLOWED_COMMANDS) {
            return "Blocked: '$baseCommand' is not in the allowed command list. Allowed: ${ALLOWED_COMMANDS.sorted().joinToString(", ")}"
        }

        return null // Command is allowed
    }
}
