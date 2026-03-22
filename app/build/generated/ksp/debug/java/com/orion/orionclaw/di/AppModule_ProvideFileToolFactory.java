package com.orion.orionclaw.di;

import com.orion.orionclaw.tools.FileTool;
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
public final class AppModule_ProvideFileToolFactory implements Factory<FileTool> {
  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public AppModule_ProvideFileToolFactory(Provider<WorkspaceManager> workspaceManagerProvider) {
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  @Override
  public FileTool get() {
    return provideFileTool(workspaceManagerProvider.get());
  }

  public static AppModule_ProvideFileToolFactory create(
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new AppModule_ProvideFileToolFactory(workspaceManagerProvider);
  }

  public static FileTool provideFileTool(WorkspaceManager workspaceManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideFileTool(workspaceManager));
  }
}
