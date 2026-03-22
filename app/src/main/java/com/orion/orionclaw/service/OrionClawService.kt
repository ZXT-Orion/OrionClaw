package com.orion.orionclaw.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.orion.orionclaw.IOrionClaw
import com.orion.orionclaw.IOrionClawCallback
import com.orion.orionclaw.agent.AgentLoop
import com.orion.orionclaw.security.AppWhitelist
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.security.PermissionGate
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * Bound Service for external app communication via AIDL.
 * Security: checks Kill Switch, external enabled flag, and app whitelist.
 */
@AndroidEntryPoint
class OrionClawService : Service() {

    companion object {
        private const val TAG = "OrionClawService"
    }

    @Inject lateinit var agentLoop: AgentLoop
    @Inject lateinit var permissionGate: PermissionGate
    @Inject lateinit var appWhitelist: AppWhitelist

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val binder = object : IOrionClaw.Stub() {

        override fun sendMessage(message: String?): String {
            if (!checkAccess()) return "Access denied"
            if (message.isNullOrBlank()) return "Empty message"

            // Synchronous execution (blocks caller's thread)
            return runBlocking {
                val result = StringBuilder()
                // Run agent and collect final response
                agentLoop.run(message)
                agentLoop.events.collect { event ->
                    when (event) {
                        is AgentLoop.Event.AssistantText -> result.append(event.text)
                        is AgentLoop.Event.Error -> result.append("[Error] ${event.message}")
                        is AgentLoop.Event.Done -> return@collect
                        else -> { /* skip tool events for sync mode */ }
                    }
                }
                result.toString()
            }
        }

        override fun sendMessageAsync(message: String?, callback: IOrionClawCallback?) {
            if (!checkAccess()) {
                callback?.onError("Access denied")
                return
            }
            if (message.isNullOrBlank()) {
                callback?.onError("Empty message")
                return
            }

            serviceScope.launch {
                try {
                    agentLoop.run(message)
                    agentLoop.events.collect { event ->
                        when (event) {
                            is AgentLoop.Event.AssistantText -> callback?.onReply(event.text)
                            is AgentLoop.Event.ToolUse -> callback?.onToolUse(event.name, event.args)
                            is AgentLoop.Event.Error -> callback?.onError(event.message)
                            is AgentLoop.Event.Done -> return@collect
                            else -> {}
                        }
                    }
                } catch (e: Exception) {
                    callback?.onError("Service error: ${e.message}")
                }
            }
        }

        override fun isReady(): Boolean {
            return checkAccess()
        }

        private fun checkAccess(): Boolean {
            // Kill Switch
            if (KillSwitch.isActive.value) {
                Log.w(TAG, "Access denied: Kill Switch active")
                return false
            }

            // External interface must be enabled
            if (!permissionGate.isExternalAllowed()) {
                Log.w(TAG, "Access denied: External interface disabled")
                return false
            }

            // Caller must be in whitelist
            if (!appWhitelist.isCallerAllowed()) {
                Log.w(TAG, "Access denied: Caller not in whitelist")
                return false
            }

            return true
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.i(TAG, "Service bound")
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
