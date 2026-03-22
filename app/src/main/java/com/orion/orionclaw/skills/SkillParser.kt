package com.orion.orionclaw.skills

/**
 * Parses SKILL.md files into SkillDefinition objects.
 * Format: YAML frontmatter between --- delimiters, followed by markdown body.
 */
class SkillParser {

    fun parse(content: String, source: SkillSource = SkillSource.BUNDLED): SkillDefinition? {
        val trimmed = content.trim()
        if (!trimmed.startsWith("---")) return null

        val endIndex = trimmed.indexOf("---", 3)
        if (endIndex == -1) return null

        val frontmatter = trimmed.substring(3, endIndex).trim()
        val body = trimmed.substring(endIndex + 3).trim()

        // Simple YAML-like parsing (no library dependency)
        val fields = parseFrontmatter(frontmatter)

        val name = fields["name"] ?: return null
        val description = fields["description"] ?: ""

        return SkillDefinition(
            name = name,
            description = description,
            version = fields["version"] ?: "1.0",
            triggers = parseList(fields["triggers"]),
            always = fields["always"]?.trim()?.lowercase() == "true",
            permissions = parseList(fields["permissions"]),
            body = body,
            source = source
        )
    }

    private fun parseFrontmatter(text: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        var currentKey: String? = null
        val listBuilder = StringBuilder()

        for (line in text.lines()) {
            val trimmedLine = line.trim()

            if (trimmedLine.startsWith("- ") && currentKey != null) {
                // List item
                if (listBuilder.isNotEmpty()) listBuilder.append(",")
                listBuilder.append(trimmedLine.removePrefix("- ").trim().removeSurrounding("\""))
                result[currentKey!!] = listBuilder.toString()
            } else if (trimmedLine.contains(":")) {
                // New key-value pair
                val colonIndex = trimmedLine.indexOf(':')
                val key = trimmedLine.substring(0, colonIndex).trim()
                val value = trimmedLine.substring(colonIndex + 1).trim().removeSurrounding("\"")

                if (value.isEmpty()) {
                    // List follows
                    currentKey = key
                    listBuilder.clear()
                } else {
                    currentKey = null
                    result[key] = value
                }
            }
        }

        return result
    }

    private fun parseList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
