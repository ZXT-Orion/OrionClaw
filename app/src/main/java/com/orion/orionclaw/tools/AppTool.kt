package com.orion.orionclaw.tools

import android.content.Context
import android.content.Intent
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.CapabilityManager.Capability

/**
 * Tool for launching and listing installed apps.
 */
class AppTool(
    private val context: Context,
    private val capabilityManager: CapabilityManager
) : Tool {

    override val name = "app"
    override val description = """Manage apps on the device.
Actions:
- open(package): Open an app by package name.
- list: List all installed apps with their package names."""

    override val parameters: JsonObject
        get() {
            val schema = JsonObject()
            schema.addProperty("type", "object")
            val props = JsonObject()

            val actionProp = JsonObject()
            actionProp.addProperty("type", "string")
            actionProp.addProperty("description", "Action: open or list")
            props.add("action", actionProp)

            val pkgProp = JsonObject()
            pkgProp.addProperty("type", "string")
            pkgProp.addProperty("description", "Package name for open action (e.g. 'com.tencent.mm' for WeChat)")
            props.add("package", pkgProp)

            schema.add("properties", props)
            val required = JsonArray()
            required.add("action")
            schema.add("required", required)
            return schema
        }

    override val requiresDevicePermission: Boolean = true  // open requires permission; list is safe but we keep it simple

    override suspend fun execute(args: JsonObject): ToolResult {
        if (!capabilityManager.isEnabled(Capability.APP_MANAGE)) {
            return ToolResult(
                "App Management capability is disabled. Enable it in Settings > Capabilities.",
                isError = true
            )
        }

        val action = args.get("action")?.asString
            ?: return ToolResult("Missing 'action'", isError = true)

        return when (action) {
            "open" -> openApp(args)
            "list" -> listApps()
            else -> ToolResult("Unknown action: $action", isError = true)
        }
    }

    private fun openApp(args: JsonObject): ToolResult {
        val packageName = args.get("package")?.asString
            ?: return ToolResult("Missing 'package' for open", isError = true)

        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return ToolResult("App not found: $packageName", isError = true)

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return ToolResult("Opened $packageName")
    }

    private fun listApps(): ToolResult {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { "${pm.getApplicationLabel(it)} (${it.packageName})" }
            .sorted()

        return ToolResult("Installed apps (${apps.size}):\n${apps.joinToString("\n")}")
    }
}
