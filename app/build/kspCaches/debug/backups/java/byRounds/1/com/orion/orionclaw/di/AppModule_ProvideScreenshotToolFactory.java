package com.orion.orionclaw.di;

import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.tools.ScreenshotTool;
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
public final class AppModule_ProvideScreenshotToolFactory implements Factory<ScreenshotTool> {
  private final Provider<CapabilityManager> capabilityManagerProvider;

  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public AppModule_ProvideScreenshotToolFactory(
      Provider<CapabilityManager> capabilityManagerProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    this.capabilityManagerProvider = capabilityManagerProvider;
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  @Override
  public ScreenshotTool get() {
    return provideScreenshotTool(capabilityManagerProvider.get(), workspaceManagerProvider.get());
  }

  public static AppModule_ProvideScreenshotToolFactory create(
      Provider<CapabilityManager> capabilityManagerProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new AppModule_ProvideScreenshotToolFactory(capabilityManagerProvider, workspaceManagerProvider);
  }

  public static ScreenshotTool provideScreenshotTool(CapabilityManager capabilityManager,
      WorkspaceManager workspaceManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideScreenshotTool(capabilityManager, workspaceManager));
  }
}
