package com.orion.orionclaw.di

import android.content.Context
import androidx.room.Room
import com.orion.orionclaw.accessibility.RefManager
import com.orion.orionclaw.accessibility.SnapshotBuilder
import com.orion.orionclaw.data.ConversationDao
import com.orion.orionclaw.data.MessageDao
import com.orion.orionclaw.data.OrionDatabase
import com.orion.orionclaw.security.CapabilityManager
import com.orion.orionclaw.tools.*
import com.orion.orionclaw.workspace.WorkspaceManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // === Database ===

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): OrionDatabase {
        return Room.databaseBuilder(
            context,
            OrionDatabase::class.java,
            "orionclaw.db"
        ).build()
    }

    @Provides
    fun provideConversationDao(db: OrionDatabase): ConversationDao = db.conversationDao()

    @Provides
    fun provideMessageDao(db: OrionDatabase): MessageDao = db.messageDao()

    // === Accessibility ===

    @Provides
    @Singleton
    fun provideSnapshotBuilder(): SnapshotBuilder = SnapshotBuilder()

    @Provides
    @Singleton
    fun provideRefManager(): RefManager = RefManager()

    // === Tools ===

    @Provides
    @Singleton
    fun provideDeviceTool(
        snapshotBuilder: SnapshotBuilder,
        refManager: RefManager,
        capabilityManager: CapabilityManager
    ): DeviceTool = DeviceTool(snapshotBuilder, refManager, capabilityManager)

    @Provides
    @Singleton
    fun provideScreenshotTool(
        capabilityManager: CapabilityManager,
        workspaceManager: WorkspaceManager
    ): ScreenshotTool = ScreenshotTool(capabilityManager, workspaceManager.workspaceDir)

    @Provides
    @Singleton
    fun provideAppTool(
        @ApplicationContext context: Context,
        capabilityManager: CapabilityManager
    ): AppTool = AppTool(context, capabilityManager)

    @Provides
    @Singleton
    fun provideFileTool(
        workspaceManager: WorkspaceManager
    ): FileTool = FileTool(workspaceManager)

    @Provides
    @Singleton
    fun provideShellTool(
        workspaceManager: WorkspaceManager
    ): ShellTool = ShellTool(workspaceManager.workspaceDir)

    /**
     * Provide a fully-wired ToolRegistry with all tools registered.
     */
    @Provides
    @Singleton
    fun provideToolRegistry(
        deviceTool: DeviceTool,
        screenshotTool: ScreenshotTool,
        appTool: AppTool,
        fileTool: FileTool,
        shellTool: ShellTool
    ): ToolRegistry {
        val registry = ToolRegistry()
        registry.register(deviceTool)
        registry.register(screenshotTool)
        registry.register(appTool)
        registry.register(fileTool)
        registry.register(shellTool)
        return registry
    }
}
