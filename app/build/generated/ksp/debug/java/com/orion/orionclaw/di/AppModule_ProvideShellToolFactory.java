package com.orion.orionclaw.di;

import com.orion.orionclaw.tools.ShellTool;
import com.orion.orionclaw.workspace.WorkspaceManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideShellToolFactory implements Factory<ShellTool> {
  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public AppModule_ProvideShellToolFactory(Provider<WorkspaceManager> workspaceManagerProvider) {
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  @Override
  public ShellTool get() {
    return provideShellTool(workspaceManagerProvider.get());
  }

  public static AppModule_ProvideShellToolFactory create(
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new AppModule_ProvideShellToolFactory(workspaceManagerProvider);
  }

  public static ShellTool provideShellTool(WorkspaceManager workspaceManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideShellTool(workspaceManager));
  }
}
