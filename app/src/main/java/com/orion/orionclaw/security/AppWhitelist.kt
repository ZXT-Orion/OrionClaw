package com.orion.orionclaw.security

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Binder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 外部调用 App 白名单管理
 * 只有白名单中的 App 才能通过 Bound Service 调用 OrionClaw
 */
@Singleton
class AppWhitelist @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_whitelist", Context.MODE_PRIVATE)
    private val gson = Gson()

    data class WhitelistEntry(
        val packageName: String,
        val appName: String
    )

    fun getEntries(): List<WhitelistEntry> {
        val json = prefs.getString("entries", "[]") ?: "[]"
        val type = object : TypeToken<List<WhitelistEntry>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addEntry(entry: WhitelistEntry) {
        val entries = getEntries().toMutableList()
        if (entries.none { it.packageName == entry.packageName }) {
            entries.add(entry)
            save(entries)
        }
    }

    fun removeEntry(packageName: String) {
        val entries = getEntries().toMutableList()
        entries.removeAll { it.packageName == packageName }
        save(entries)
    }

    /**
     * 验证当前 Binder 调用者是否在白名单中
     */
    fun isCallerAllowed(): Boolean {
        val callingUid = Binder.getCallingUid()
        val pm = context.packageManager
        val packages = pm.getPackagesForUid(callingUid) ?: return false

        val whitelist = getEntries().map { it.packageName }.toSet()
        return packages.any { it in whitelist }
    }

    private fun save(entries: List<WhitelistEntry>) {
        prefs.edit().putString("entries", gson.toJson(entries)).apply()
    }
}
