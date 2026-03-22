package com.orion.orionclaw.skills

import android.content.Context
import com.orion.orionclaw.workspace.WorkspaceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads Skills from three sources with priority: Bundled < Managed < Workspace.
 * Same-name skills from higher priority sources override lower ones.
 *
 * Workspace skills are in the external files dir (accessible from PC via USB):
 *   /sdcard/Android/data/com.orion.orionclaw/files/skills/
 */
@Singleton
class SkillLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val workspaceManager: WorkspaceManager
) {
    private val parser = SkillParser()
    private val skills = mutableMapOf<String, SkillDefinition>()

    fun loadAll(): List<SkillDefinition> {
        skills.clear()

        // 1. Bundled skills (lowest priority) — from app assets
        loadFromAssets()

        // 2. Managed skills — installed via app UI
        loadFromDir(
            File(context.filesDir, "skills/managed"),
            SkillSource.MANAGED
        )

        // 3. Workspace skills (highest priority) — user-placed via PC/file manager
        loadFromDir(workspaceManager.skillsDir, SkillSource.WORKSPACE)

        return skills.values.toList()
    }

    fun getSkill(name: String): SkillDefinition? = skills[name]

    fun getAllSkills(): List<SkillDefinition> = skills.values.toList()

    fun getAlwaysSkills(): List<SkillDefinition> = skills.values.filter { it.always }

    fun getOnDemandSkills(): List<SkillDefinition> = skills.values.filter { !it.always }

    fun findMatchingSkills(text: String): List<SkillDefinition> {
        return skills.values.filter { skill ->
            skill.triggers.any { trigger -> text.contains(trigger, ignoreCase = true) }
        }
    }

    private fun loadFromAssets() {
        try {
            val skillDirs = context.assets.list("skills") ?: return
            for (dir in skillDirs) {
                try {
                    val content = context.assets.open("skills/$dir/SKILL.md")
                        .bufferedReader().readText()
                    parser.parse(content, SkillSource.BUNDLED)?.let { skill ->
                        skills[skill.name] = skill
                    }
                } catch (_: Exception) { }
            }
        } catch (_: Exception) { }
    }

    private fun loadFromDir(dir: File, source: SkillSource) {
        if (!dir.exists() || !dir.isDirectory) return

        dir.listFiles()?.filter { it.isDirectory }?.forEach { skillDir ->
            val skillFile = File(skillDir, "SKILL.md")
            if (skillFile.exists()) {
                try {
                    val content = skillFile.readText()
                    parser.parse(content, source)?.let { skill ->
                        skills[skill.name] = skill
                    }
                } catch (_: Exception) { }
            }
        }
    }
}
