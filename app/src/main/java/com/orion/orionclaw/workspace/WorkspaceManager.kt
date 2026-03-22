package com.orion.orionclaw.workspace

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages OrionClaw's external file directory structure.
 *
 * Location: /sdcard/Android/data/com.orion.orionclaw/files/
 * This directory is accessible from a computer via USB, so users can
 * drop in skills, edit ORIONCLAW.md, etc. directly from their PC.
 *
 * Directory layout:
 *   OrionClaw/
 *   ├── ORIONCLAW.md        — Custom instructions for AI (like CLAUDE.md)
 *   ├── skills/             — User skill definitions (SKILL.md + code)
 *   ├── workspace/          — AI's working files (notes, temp data)
 *   ├── memory/             — AI's persistent memory across conversations
 *   └── README.txt          — Explains the directory structure
 */
@Singleton
class WorkspaceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Root of the external files dir, visible from PC via USB */
    val root: File
        get() = context.getExternalFilesDir(null)
            ?: File(context.filesDir, "external_fallback")

    val skillsDir: File get() = File(root, "skills")
    val workspaceDir: File get() = File(root, "workspace")
    val memoryDir: File get() = File(root, "memory")
    val instructionsFile: File get() = File(root, "ORIONCLAW.md")

    /**
     * Initialize directory structure on first launch.
     * Creates dirs and default files if they don't exist.
     */
    fun init() {
        root.mkdirs()
        skillsDir.mkdirs()
        workspaceDir.mkdirs()
        memoryDir.mkdirs()

        if (!instructionsFile.exists()) {
            instructionsFile.writeText(DEFAULT_INSTRUCTIONS)
        }

        val readmeFile = File(root, "README.txt")
        if (!readmeFile.exists()) {
            readmeFile.writeText(README_CONTENT)
        }

        val memoryFile = File(memoryDir, "MEMORY.md")
        if (!memoryFile.exists()) {
            memoryFile.writeText(DEFAULT_MEMORY)
        }
    }

    /**
     * Read the custom instructions file (ORIONCLAW.md).
     * Returns null if the file doesn't exist or is empty.
     */
    fun readInstructions(): String? {
        if (!instructionsFile.exists()) return null
        val content = instructionsFile.readText().trim()
        return content.ifEmpty { null }
    }

    /**
     * Read the AI memory file.
     */
    fun readMemory(): String? {
        val file = File(memoryDir, "MEMORY.md")
        if (!file.exists()) return null
        val content = file.readText().trim()
        return content.ifEmpty { null }
    }

    companion object {
        private val DEFAULT_INSTRUCTIONS = """
# OrionClaw Custom Instructions

This file controls how OrionClaw behaves. Edit it to customize the AI's personality,
set rules, or add context about how you want it to operate.

Similar to CLAUDE.md for Claude Code, anything written here will be included in the
AI's system prompt every time it responds.

## Examples

You can add things like:
- Preferred language for responses
- Default behaviors or restrictions
- Context about your phone setup or apps
- Frequently used commands or workflows

## How to edit

1. Connect your phone to a computer via USB
2. Navigate to: Android/data/com.orion.orionclaw/files/
3. Edit this file with any text editor
4. Changes take effect on the next conversation

---

(Write your instructions below this line)

""".trimIndent()

        private val README_CONTENT = """
OrionClaw - AI Phone Assistant
==============================

This is OrionClaw's working directory. You can access these files
from a computer by connecting your phone via USB.

Directory Structure:
--------------------

ORIONCLAW.md
  Custom instructions for the AI. Similar to CLAUDE.md in Claude Code.
  Edit this file to control how OrionClaw behaves.

skills/
  Skill definitions. Each skill is a folder containing a SKILL.md file.
  Drop skill folders here to add new capabilities.

  Example structure:
    skills/
      reminder/
        SKILL.md       (required - skill definition)
        code.kt        (optional - Kotlin implementation)
      translator/
        SKILL.md

workspace/
  The AI's working directory. OrionClaw reads and writes files here
  for tasks like note-taking, data processing, etc.

memory/
  The AI's persistent memory across conversations.
  MEMORY.md stores key information the AI remembers.

""".trimIndent()

        private val DEFAULT_MEMORY = """
# OrionClaw Memory

This file stores information that OrionClaw remembers across conversations.
The AI will read this at the start of each conversation and update it as needed.

(AI-managed content below)

""".trimIndent()
    }
}
