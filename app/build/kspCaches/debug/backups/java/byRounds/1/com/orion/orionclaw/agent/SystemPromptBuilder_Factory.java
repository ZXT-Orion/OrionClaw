package com.orion.orionclaw.agent;

import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.security.PermissionGate;
import com.orion.orionclaw.skills.SkillLoader;
import com.orion.orionclaw.tools.ToolRegistry;
import com.orion.orionclaw.workspace.WorkspaceManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class SystemPromptBuilder_Factory implements Factory<SystemPromptBuilder> {
  private final Provider<ToolRegistry> toolRegistryProvider;

  private final Provider<PermissionGate> permissionGateProvider;

  private final Provider<CapabilityManager> capabilityManagerProvider;

  private final Provider<SkillLoader> skillLoaderProvider;

  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public SystemPromptBuilder_Factory(Provider<ToolRegistry> toolRegistryProvider,
      Provider<PermissionGate> permissionGateProvider,
      Provider<CapabilityManager> capabilityManagerProvider,
      Provider<SkillLoader> skillLoaderProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    this.toolRegistryProvider = toolRegistryProvider;
    this.permissionGateProvider = permissionGateProvider;
    this.capabilityManagerProvider = capabilityManagerProvider;
    this.skillLoaderProvider = skillLoaderProvider;
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  @Override
  public SystemPromptBuilder get() {
    return newInstance(toolRegistryProvider.get(), permissionGateProvider.get(), capabilityManagerProvider.get(), skillLoaderProvider.get(), workspaceManagerProvider.get());
  }

  public static SystemPromptBuilder_Factory create(Provider<ToolRegistry> toolRegistryProvider,
      Provider<PermissionGate> permissionGateProvider,
      Provider<CapabilityManager> capabilityManagerProvider,
      Provider<SkillLoader> skillLoaderProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new SystemPromptBuilder_Factory(toolRegistryProvider, permissionGateProvider, capabilityManagerProvider, skillLoaderProvider, workspaceManagerProvider);
  }

  public static SystemPromptBuilder newInstance(ToolRegistry toolRegistry,
      PermissionGate permissionGate, CapabilityManager capabilityManager, SkillLoader skillLoader,
      WorkspaceManager workspaceManager) {
    return new SystemPromptBuilder(toolRegistry, permissionGate, capabilityManager, skillLoader, workspaceManager);
  }
}
