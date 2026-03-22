package com.orion.orionclaw.skills

/**
 * Data model for a loaded Skill.
 * Parsed from SKILL.md frontmatter + body.
 */
data class SkillDefinition(
    val name: String,
    val description: String,
    val version: String = "1.0",
    val triggers: List<String> = emptyList(),
    val always: Boolean = false,      // true = always inject into system prompt
    val permissions: List<String> = emptyList(),
    val body: String = "",            // The full markdown body (instructions for AI)
    val source: SkillSource = SkillSource.BUNDLED
)

enum class SkillSource {
    BUNDLED,    // From app assets
    MANAGED,    // Installed via app
    WORKSPACE   // User-placed files
}
