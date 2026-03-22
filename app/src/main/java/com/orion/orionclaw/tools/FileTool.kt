package com.orion.orionclaw.tools

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.orion.orionclaw.workspace.WorkspaceManager
import java.io.File

/**
 * Tool for reading and writing files in OrionClaw's external directory.
 * Files are stored in the app's external files dir, which is accessible
 * from a computer via USB at: Android/data/com.orion.orionclaw/files/
 */
class FileTool(private val workspaceManager: WorkspaceManager) : Tool {

    override val name = "file"
    override val description = """Read and write files in OrionClaw's external directory.
Actions:
- read(path): Read a file's content.
- write(path, content): Write content to a file.
- list(path): List files in a directory. Use "." or "" for root.
Base directory: ${workspaceManager.root.absolutePath}
Subdirectories: workspace/ (working files), skills/ (skill definitions), memory/ (persistent memory)
All files are accessible from a computer via USB."""

    override val parameters: JsonObject
        get() {
            val schema = JsonObject()
            schema.addProperty("type", "object")
            val props = JsonObject()

            val actionProp = JsonObject()
            actionProp.addProperty("type", "string")
            actionProp.addProperty("description", "Action: read, write, or list")
            props.add("action", actionProp)

            val pathProp = JsonObject()
            pathProp.addProperty("type", "string")
            pathProp.addProperty("description", "File/directory path relative to OrionClaw root (e.g. 'workspace/notes.txt', 'memory/MEMORY.md', 'ORIONCLAW.md')")
            props.add("path", pathProp)

            val contentProp = JsonObject()
            contentProp.addProperty("type", "string")
            contentProp.addProperty("description", "Content to write (for write action)")
            props.add("content", contentProp)

            schema.add("properties", props)
            val required = JsonArray()
            required.add("action")
            required.add("path")
            schema.add("required", required)
            return schema
        }

    override val requiresDevicePermission: Boolean = false

    override suspend fun execute(args: JsonObject): ToolResult {
        val action = args.get("action")?.asString
            ?: return ToolResult("Missing 'action'", isError = true)
        val path = args.get("path")?.asString ?: ""

        // Security: prevent path traversal outside root
        if (path.contains("..")) {
            return ToolResult("Path traversal not allowed", isError = true)
        }

        val root = workspaceManager.root
        val target = if (path.isBlank() || path == ".") root else File(root, path)

        // Verify resolved path is within root
        if (!target.canonicalPath.startsWith(root.canonicalPath)) {
            return ToolResult("Path outside allowed directory", isError = true)
        }

        return when (action) {
            "read" -> {
                if (!target.exists()) ToolResult("File not found: $path", isError = true)
                else if (target.isDirectory) ToolResult("'$path' is a directory, use 'list' action", isError = true)
                else ToolResult(target.readText())
            }
            "write" -> {
                val content = args.get("content")?.asString
                    ?: return ToolResult("Missing 'content' for write", isError = true)
                target.parentFile?.mkdirs()
                target.writeText(content)
                ToolResult("Written ${content.length} chars to $path")
            }
            "list" -> {
                val dir = if (target.isDirectory) target else target.parentFile ?: root
                if (!dir.exists()) ToolResult("Directory not found: $path", isError = true)
                else {
                    val entries = dir.listFiles()?.map { entry ->
                        val type = if (entry.isDirectory) "[dir] " else "[file]"
                        val size = if (entry.isFile) " (${entry.length()} bytes)" else ""
                        "$type ${entry.name}$size"
                    }?.sorted() ?: emptyList()
                    ToolResult("${dir.absolutePath}:\n${entries.joinToString("\n")}")
                }
            }
            else -> ToolResult("Unknown action: $action", isError = true)
        }
    }
}
