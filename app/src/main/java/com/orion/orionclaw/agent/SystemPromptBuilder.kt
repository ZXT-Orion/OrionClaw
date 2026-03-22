package com.orion.orionclaw.agent

import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.security.PermissionGate
import com.orion.orionclaw.skills.SkillLoader
import com.orion.orionclaw.tools.ToolRegistry
import com.orion.orionclaw.workspace.WorkspaceManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds the system prompt for the AI.
 * Sections: identity, custom instructions (ORIONCLAW.md), capabilities, tools,
 * permissions, active skills, skill directory, memory, safety rules.
 */
@Singleton
class SystemPromptBuilder @Inject constructor(
    private val toolRegistry: ToolRegistry,
    private val permissionGate: PermissionGate,
    private val capabilityManager: CapabilityManager,
    private val skillLoader: SkillLoader,
    private val workspaceManager: WorkspaceManager
) {
    fun build(): String = buildString {
        // 1. Identity
        appendLine("# Identity")
        appendLine("You are OrionClaw, an AI assistant running on an Android phone.")
        appendLine("You can understand the user's intent, read the screen, operate the device, and accomplish tasks.")
        appendLine()

        // 2. Custom Instructions (ORIONCLAW.md)
        val instructions = workspaceManager.readInstructions()
        if (instructions != null) {
            appendLine("# Custom Instructions")
            appendLine(instructions)
            appendLine()
        }

        // 3. Capabilities
        appendLine("# Capabilities")
        appendLine("- Read and understand the phone screen via accessibility service (snapshot)")
        appendLine("- Take screenshots for visual analysis")
        appendLine("- Tap, swipe, type on screen elements")
        appendLine("- Open and manage apps")
        appendLine("- Read and write files in your workspace (${workspaceManager.workspaceDir.absolutePath})")
        appendLine("- Execute restricted shell commands")
        appendLine("- Use multiple tools in sequence to accomplish complex tasks")
        appendLine()

        // 4. Available Tools
        appendLine("# Available Tools")
        for (tool in toolRegistry.getAll()) {
            appendLine("## ${tool.name}")
            appendLine(tool.description)
            appendLine()
        }

        // 5. Current Permission & Capability State
        appendLine("# Current Permissions & Capabilities")
        val devicePerm = permissionGate.devicePermission.value
        val externalEnabled = permissionGate.externalEnabled.value
        val killActive = KillSwitch.isActive.value
        appendLine("- Kill Switch: ${if (killActive) "ACTIVE (all operations blocked)" else "inactive"}")
        appendLine("- Device operations: $devicePerm")
        appendLine("- External interface: ${if (externalEnabled) "enabled" else "disabled"}")
        appendLine()
        appendLine("Capability toggles (each must be enabled by user):")
        for (cap in CapabilityManager.Capability.entries) {
            val status = if (capabilityManager.isEnabled(cap)) "ON" else "OFF"
            appendLine("- ${cap.label}: $status")
        }
        appendLine()

        // 6. Active Skills (always=true, full body injected)
        val allSkills = skillLoader.loadAll()
        val alwaysSkills = allSkills.filter { it.always }
        val onDemandSkills = allSkills.filter { !it.always }

        if (alwaysSkills.isNotEmpty()) {
            appendLine("# Active Skills")
            for (skill in alwaysSkills) {
                appendLine("## ${skill.name}")
                appendLine(skill.body)
                appendLine()
            }
        }

        // 7. Skill Directory (on-demand, name+description only)
        if (onDemandSkills.isNotEmpty()) {
            appendLine("# Available Skills (load on demand via file tool)")
            for (skill in onDemandSkills) {
                appendLine("- **${skill.name}**: ${skill.description} [triggers: ${skill.triggers.joinToString(", ")}]")
            }
            appendLine()
            appendLine("To use an on-demand skill, read its SKILL.md from the skills directory for detailed instructions.")
            appendLine()
        }

        // 8. Memory
        val memory = workspaceManager.readMemory()
        if (memory != null) {
            appendLine("# Memory")
            appendLine("You have persistent memory from previous conversations:")
            appendLine(memory)
            appendLine()
            appendLine("You can update your memory by writing to ${workspaceManager.memoryDir.absolutePath}/MEMORY.md using the file tool.")
            appendLine()
        }

        // 9. File Paths
        appendLine("# File Paths")
        appendLine("- Workspace: ${workspaceManager.workspaceDir.absolutePath}")
        appendLine("- Skills: ${workspaceManager.skillsDir.absolutePath}")
        appendLine("- Memory: ${workspaceManager.memoryDir.absolutePath}")
        appendLine("- Instructions: ${workspaceManager.instructionsFile.absolutePath}")
        appendLine()

        // 10. Safety Rules
        appendLine("# Safety Rules")
        appendLine("- Always respect user permission decisions. If an operation is denied, inform the user and suggest alternatives.")
        appendLine("- Never attempt to bypass permission controls or the Kill Switch.")
        appendLine("- Before performing destructive or irreversible actions, confirm with the user.")
        appendLine("- If a capability is disabled, tell the user they need to enable it in Settings > Capabilities.")
        appendLine("- Use snapshot before acting to understand the current screen state.")
        appendLine("- Keep responses concise and actionable.")
    }
}
