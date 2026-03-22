package com.orion.orionclaw.tools

import com.google.gson.JsonObject
import com.orion.orionclaw.accessibility.OrionAccessibilityService
import com.orion.orionclaw.accessibility.RefManager
import com.orion.orionclaw.accessibility.SnapshotBuilder
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.CapabilityManager.Capability

/**
 * Unified device control tool — the core of OrionClaw.
 *
 * Screen reading (no permission needed):
 *   - snapshot:     UI tree with [ref] IDs (for subsequent actions)
 *   - read_screen:  Structured text of everything visible on screen
 *   - get_text:     Flat text extraction (all visible text, one per line)
 *
 * Device actions (requires permission):
 *   - tap(ref):         Tap an element by ref ID
 *   - type(ref, text):  Type text into an editable element
 *   - swipe(direction): Swipe up/down/left/right
 *   - back:             Press Back button
 *   - home:             Press Home button
 *
 * The read capabilities are equivalent to `adb shell uiautomator dump` —
 * same AccessibilityNodeInfo data source, but runs in-process without root/ADB.
 */
class DeviceTool(
    private val snapshotBuilder: SnapshotBuilder,
    private val refManager: RefManager,
    private val capabilityManager: CapabilityManager
) : Tool {

    override val name = "device"
    override val description = """Interact with the Android device. This is OrionClaw's core capability.

Screen reading (read-only, no permission needed):
- snapshot: Get the UI tree with [ref] IDs like [e1], [e2]. Use refs for tap/type actions.
- read_screen: Get all visible screen content as structured readable text.
- get_text: Get flat text extraction — all visible text, one item per line.

Device actions (requires user permission):
- tap(ref): Tap an element by its ref ID from snapshot.
- type(ref, text): Type text into an editable field.
- swipe(direction): Swipe the screen. direction: up/down/left/right.
- back: Press the Back button.
- home: Press the Home button.

Typical workflow: snapshot → read what's on screen → tap/type to interact → snapshot again to verify."""

    override val parameters: JsonObject
        get() {
            val schema = JsonObject()
            schema.addProperty("type", "object")
            val props = JsonObject()

            val actionProp = JsonObject()
            actionProp.addProperty("type", "string")
            actionProp.addProperty("description", "Action: snapshot, read_screen, get_text, tap, type, swipe, back, home")
            props.add("action", actionProp)

            val refProp = JsonObject()
            refProp.addProperty("type", "string")
            refProp.addProperty("description", "Element ref ID (e.g. 'e5') for tap/type actions")
            props.add("ref", refProp)

            val textProp = JsonObject()
            textProp.addProperty("type", "string")
            textProp.addProperty("description", "Text to type (for type action)")
            props.add("text", textProp)

            val dirProp = JsonObject()
            dirProp.addProperty("type", "string")
            dirProp.addProperty("description", "Swipe direction: up, down, left, right")
            props.add("direction", dirProp)

            schema.add("properties", props)
            val required = com.google.gson.JsonArray()
            required.add("action")
            schema.add("required", required)
            return schema
        }

    override val requiresDevicePermission: Boolean = false

    override suspend fun execute(args: JsonObject): ToolResult {
        val action = args.get("action")?.asString
            ?: return ToolResult("Missing 'action' parameter", isError = true)

        // Check capability: read actions need SCREEN_READ, write actions need DEVICE_CONTROL
        val isReadAction = action in setOf("snapshot", "read_screen", "get_text")
        if (isReadAction && !capabilityManager.isEnabled(Capability.SCREEN_READ)) {
            return ToolResult(
                "Screen Reading capability is disabled. Enable it in Settings > Capabilities.",
                isError = true
            )
        }
        if (!isReadAction && !capabilityManager.isEnabled(Capability.DEVICE_CONTROL)) {
            return ToolResult(
                "Device Control capability is disabled. Enable it in Settings > Capabilities.",
                isError = true
            )
        }

        val service = OrionAccessibilityService.getInstance()
            ?: return ToolResult("Accessibility service not running. Please enable it in Settings.", isError = true)

        return when (action) {
            // Read-only actions
            "snapshot" -> executeSnapshot(service)
            "read_screen" -> executeReadScreen(service)
            "get_text" -> executeGetText(service)
            // Device actions
            "tap" -> executeTap(service, args)
            "type" -> executeType(service, args)
            "swipe" -> executeSwipe(service, args)
            "back" -> {
                service.pressBack()
                ToolResult("Pressed Back")
            }
            "home" -> {
                service.pressHome()
                ToolResult("Pressed Home")
            }
            else -> ToolResult("Unknown action: $action", isError = true)
        }
    }

    /**
     * Check if a specific action requires device permission.
     * Read-only actions (snapshot/read_screen/get_text) are free.
     */
    fun actionRequiresPermission(args: JsonObject): Boolean {
        val action = args.get("action")?.asString ?: return false
        return action !in setOf("snapshot", "read_screen", "get_text")
    }

    private fun executeSnapshot(service: OrionAccessibilityService): ToolResult {
        val root = service.getRootNode()
            ?: return ToolResult("Could not get screen content")
        val (text, refs) = snapshotBuilder.build(root)
        refManager.updateRefs(refs)
        return ToolResult(text)
    }

    private fun executeReadScreen(service: OrionAccessibilityService): ToolResult {
        val root = service.getRootNode()
            ?: return ToolResult("Could not get screen content")
        return ToolResult(snapshotBuilder.readScreen(root))
    }

    private fun executeGetText(service: OrionAccessibilityService): ToolResult {
        val root = service.getRootNode()
            ?: return ToolResult("Could not get screen content")
        val text = snapshotBuilder.extractText(root)
        return if (text.isBlank()) ToolResult("(no text visible on screen)")
        else ToolResult(text)
    }

    private fun executeTap(service: OrionAccessibilityService, args: JsonObject): ToolResult {
        val refId = args.get("ref")?.asString
            ?: return ToolResult("Missing 'ref' for tap action", isError = true)
        val ref = refManager.getRef(refId)
            ?: return ToolResult("Element ref '$refId' not found. Run snapshot first.", isError = true)

        val centerX = ref.bounds.exactCenterX()
        val centerY = ref.bounds.exactCenterY()
        service.performTap(centerX, centerY)
        return ToolResult("Tapped [$refId] at ($centerX, $centerY)")
    }

    private fun executeType(service: OrionAccessibilityService, args: JsonObject): ToolResult {
        val refId = args.get("ref")?.asString
            ?: return ToolResult("Missing 'ref' for type action", isError = true)
        val text = args.get("text")?.asString
            ?: return ToolResult("Missing 'text' for type action", isError = true)
        val ref = refManager.getRef(refId)
            ?: return ToolResult("Element ref '$refId' not found. Run snapshot first.", isError = true)

        val node = ref.node
        if (node.isEditable) {
            val arguments = android.os.Bundle().apply {
                putCharSequence(
                    android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    text
                )
            }
            node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
            return ToolResult("Typed '$text' into [$refId]")
        }

        val centerX = ref.bounds.exactCenterX()
        val centerY = ref.bounds.exactCenterY()
        service.performTap(centerX, centerY)
        return ToolResult("Tapped [$refId] (element not editable)", isError = true)
    }

    private fun executeSwipe(service: OrionAccessibilityService, args: JsonObject): ToolResult {
        val direction = args.get("direction")?.asString
            ?: return ToolResult("Missing 'direction' for swipe", isError = true)

        val screenWidth = 1080f
        val screenHeight = 2340f
        val cx = screenWidth / 2
        val cy = screenHeight / 2
        val distance = screenHeight * 0.3f

        val (sx, sy, ex, ey) = when (direction) {
            "up" -> listOf(cx, cy + distance, cx, cy - distance)
            "down" -> listOf(cx, cy - distance, cx, cy + distance)
            "left" -> listOf(cx + distance, cy, cx - distance, cy)
            "right" -> listOf(cx - distance, cy, cx + distance, cy)
            else -> return ToolResult("Invalid direction: $direction. Use up/down/left/right", isError = true)
        }

        service.performSwipe(sx, sy, ex, ey)
        return ToolResult("Swiped $direction")
    }
}
