package com.orion.orionclaw

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.workspace.WorkspaceManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class OrionClawApp : Application() {

    companion object {
        const val CHANNEL_SERVICE = "service_notification"
    }

    @Inject lateinit var workspaceManager: WorkspaceManager

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        KillSwitch.init(this)
        workspaceManager.init()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val serviceChannel = NotificationChannel(
            CHANNEL_SERVICE,
            "OrionClaw Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "OrionClaw background service and Kill Switch notification"
        }

        manager.createNotificationChannel(serviceChannel)
    }
}
