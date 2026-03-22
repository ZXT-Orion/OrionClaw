package com.orion.orionclaw.tools

import android.graphics.Bitmap
import android.os.Build
import android.util.Base64
import com.google.gson.JsonObject
import com.orion.orionclaw.accessibility.OrionAccessibilityService
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.CapabilityManager.Capability
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.coroutines.resume

/**
 * Takes screenshots using AccessibilityService.takeScreenshot() (API 30+).
 * Returns the image as a base64 data URI or saves to workspace.
 */
class ScreenshotTool(
    private val capabilityManager: CapabilityManager,
    private val workspaceDir: File?
) : Tool {

    override val name = "screenshot"
    override val description = """Capture the current screen as an image.
Actions:
- take: Take a screenshot. Returns base64-encoded image data.
- save(path): Take a screenshot and save to workspace. path is relative to workspace/.

Requires the Screenshot capability to be enabled in Settings."""

    override val parameters: JsonObject
        get() {
            val schema = JsonObject()
            schema.addProperty("type", "object")
            val props = JsonObject()

            val actionProp = JsonObject()
            actionProp.addProperty("type", "string")
            actionProp.addProperty("description", "Action: take or save")
            props.add("action", actionProp)

            val pathProp = JsonObject()
            pathProp.addProperty("type", "string")
            pathProp.addProperty("description", "File path relative to workspace/ (for save action)")
            props.add("path", pathProp)

            schema.add("properties", props)
            val required = com.google.gson.JsonArray()
            required.add("action")
            schema.add("required", required)
            return schema
        }

    override val requiresDevicePermission: Boolean = true

    override suspend fun execute(args: JsonObject): ToolResult {
        // Capability check
        if (!capabilityManager.isEnabled(Capability.SCREENSHOT)) {
            return ToolResult(
                "Screenshot capability is disabled. Enable it in Settings > Capabilities.",
                isError = true
            )
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return ToolResult(
                "Screenshot requires Android 11 (API 30) or higher.",
                isError = true
            )
        }

        val action = args.get("action")?.asString
            ?: return ToolResult("Missing 'action' parameter", isError = true)

        val service = OrionAccessibilityService.getInstance()
            ?: return ToolResult("Accessibility service not running.", isError = true)

        return when (action) {
            "take" -> takeScreenshot(service)
            "save" -> saveScreenshot(service, args)
            else -> ToolResult("Unknown action: $action", isError = true)
        }
    }

    private suspend fun takeScreenshot(service: OrionAccessibilityService): ToolResult {
        val bitmap = service.takeScreenshotAsync()
            ?: return ToolResult("Failed to capture screenshot", isError = true)

        val base64 = bitmapToBase64(bitmap)
        bitmap.recycle()
        return ToolResult("data:image/png;base64,$base64")
    }

    private suspend fun saveScreenshot(service: OrionAccessibilityService, args: JsonObject): ToolResult {
        val path = args.get("path")?.asString
            ?: return ToolResult("Missing 'path' for save action", isError = true)

        if (path.contains("..")) {
            return ToolResult("Path traversal not allowed", isError = true)
        }

        val wsDir = workspaceDir
            ?: return ToolResult("Workspace directory not available", isError = true)

        val bitmap = service.takeScreenshotAsync()
            ?: return ToolResult("Failed to capture screenshot", isError = true)

        val file = File(wsDir, path)
        file.parentFile?.mkdirs()
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        return ToolResult("Screenshot saved to workspace/$path")
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }
}
