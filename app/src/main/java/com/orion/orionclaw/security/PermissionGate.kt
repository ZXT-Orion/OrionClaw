package com.orion.orionclaw.security

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class PermissionLevel {
    DENIED,   // 禁止 — AI不能执行任何设备操作
    ASK,      // 询问 — 每次操作弹窗确认
    ALLOWED   // 允许 — 自动执行
}

/**
 * 三级权限门控
 * 所有设备操作类Tool调用前必须经过此门
 */
@Singleton
class PermissionGate @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("permission_gate", Context.MODE_PRIVATE)

    private val _devicePermission = MutableStateFlow(loadDevicePermission())
    val devicePermission: StateFlow<PermissionLevel> = _devicePermission

    private val _externalEnabled = MutableStateFlow(prefs.getBoolean("external_enabled", false))
    val externalEnabled: StateFlow<Boolean> = _externalEnabled

    // 挂起回调：询问模式下等待用户确认
    @Volatile
    var pendingConfirmation: ((Boolean) -> Unit)? = null

    /**
     * 检查设备操作是否允许
     * @return true=允许执行, false=拒绝
     */
    suspend fun checkDeviceOperation(toolName: String, description: String): Boolean {
        // Kill Switch 激活时一律拒绝
        if (KillSwitch.isActive.value) return false

        return when (_devicePermission.value) {
            PermissionLevel.DENIED -> false
            PermissionLevel.ALLOWED -> true
            PermissionLevel.ASK -> {
                // 发出确认请求，等待UI层响应
                kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                    _pendingRequest.value = PermissionRequest(toolName, description) { allowed ->
                        cont.resumeWith(Result.success(allowed))
                    }
                }
            }
        }
    }

    /**
     * 检查外部接口调用是否允许
     */
    fun isExternalAllowed(): Boolean {
        if (KillSwitch.isActive.value) return false
        return _externalEnabled.value
    }

    fun setDevicePermission(level: PermissionLevel) {
        _devicePermission.value = level
        prefs.edit().putString("device_permission", level.name).apply()
    }

    fun setExternalEnabled(enabled: Boolean) {
        _externalEnabled.value = enabled
        prefs.edit().putBoolean("external_enabled", enabled).apply()
    }

    private fun loadDevicePermission(): PermissionLevel {
        val name = prefs.getString("device_permission", PermissionLevel.ASK.name)
        return try { PermissionLevel.valueOf(name!!) } catch (_: Exception) { PermissionLevel.ASK }
    }

    // 权限确认请求（UI层观察并弹窗）
    data class PermissionRequest(
        val toolName: String,
        val description: String,
        val callback: (Boolean) -> Unit
    )

    private val _pendingRequest = MutableStateFlow<PermissionRequest?>(null)
    val pendingRequest: StateFlow<PermissionRequest?> = _pendingRequest

    fun respondToRequest(allowed: Boolean) {
        _pendingRequest.value?.callback?.invoke(allowed)
        _pendingRequest.value = null
    }
}
