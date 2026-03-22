package com.orion.orionclaw.security

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import com.orion.orionclaw.OrionClawApp
import com.orion.orionclaw.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 一键禁止开关
 * 按下后：终止AgentLoop、切断外部接口、设备操作设为DENIED
 * 状态持久化，重启后仍然生效
 */
object KillSwitch {
    private const val NOTIFICATION_ID = 9999
    private const val PREFS_NAME = "kill_switch"

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    // AgentLoop 可以观察此值来中断执行
    private val _shouldAbort = MutableStateFlow(false)
    val shouldAbort: StateFlow<Boolean> = _shouldAbort

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _isActive.value = prefs.getBoolean("active", false)
        showPersistentNotification(context)
    }

    /**
     * 激活 Kill Switch — 紧急停止一切
     */
    fun activate(context: Context) {
        _isActive.value = true
        _shouldAbort.value = true
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean("active", true).apply()
        showPersistentNotification(context)
    }

    /**
     * 解除 Kill Switch
     */
    fun deactivate(context: Context) {
        _isActive.value = false
        _shouldAbort.value = false
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean("active", false).apply()
        showPersistentNotification(context)
    }

    /**
     * 重置 abort 标志（新的 AgentLoop 开始前调用）
     */
    fun resetAbort() {
        if (!_isActive.value) {
            _shouldAbort.value = false
        }
    }

    /**
     * 通知栏常驻紧急停止按钮
     */
    fun showPersistentNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val killIntent = Intent(context, KillSwitchReceiver::class.java).apply {
            action = if (_isActive.value) "DEACTIVATE" else "ACTIVATE"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, killIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, OrionClawApp.CHANNEL_SERVICE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(if (_isActive.value) R.string.killswitch_active_title else R.string.killswitch_running_title))
            .setContentText(context.getString(if (_isActive.value) R.string.killswitch_active_text else R.string.killswitch_running_text))
            .addAction(
                R.drawable.ic_notification,
                context.getString(if (_isActive.value) R.string.killswitch_action_resume else R.string.killswitch_action_stop),
                pendingIntent
            )
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    class KillSwitchReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                "ACTIVATE" -> activate(context)
                "DEACTIVATE" -> deactivate(context)
            }
        }
    }
}
