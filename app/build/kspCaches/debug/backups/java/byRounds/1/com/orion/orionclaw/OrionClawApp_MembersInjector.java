package com.orion.orionclaw;

import com.orion.orionclaw.workspace.WorkspaceManager;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class OrionClawApp_MembersInjector implements MembersInjector<OrionClawApp> {
  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public OrionClawApp_MembersInjector(Provider<WorkspaceManager> workspaceManagerProvider) {
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  public static MembersInjector<OrionClawApp> create(
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new OrionClawApp_MembersInjector(workspaceManagerProvider);
  }

  @Override
  public void injectMembers(OrionClawApp instance) {
    injectWorkspaceManager(instance, workspaceManagerProvider.get());
  }

  @InjectedFieldSignature("com.orion.orionclaw.OrionClawApp.workspaceManager")
  public static void injectWorkspaceManager(OrionClawApp instance,
      WorkspaceManager workspaceManager) {
    instance.workspaceManager = workspaceManager;
  }
}
