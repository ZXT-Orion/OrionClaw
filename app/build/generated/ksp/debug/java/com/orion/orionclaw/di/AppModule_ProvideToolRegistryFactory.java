package com.orion.orionclaw.di;

import com.orion.orionclaw.tools.AppTool;
import com.orion.orionclaw.tools.DeviceTool;
import com.orion.orionclaw.tools.FileTool;
import com.orion.orionclaw.tools.ScreenshotTool;
import com.orion.orionclaw.tools.ShellTool;
import com.orion.orionclaw.tools.ToolRegistry;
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
public final class AppModule_ProvideToolRegistryFactory implements Factory<ToolRegistry> {
  private final Provider<DeviceTool> deviceToolProvider;

  private final Provider<ScreenshotTool> screenshotToolProvider;

  private final Provider<AppTool> appToolProvider;

  private final Provider<FileTool> fileToolProvider;

  private final Provider<ShellTool> shellToolProvider;

  public AppModule_ProvideToolRegistryFactory(Provider<DeviceTool> deviceToolProvider,
      Provider<ScreenshotTool> screenshotToolProvider, Provider<AppTool> appToolProvider,
      Provider<FileTool> fileToolProvider, Provider<ShellTool> shellToolProvider) {
    this.deviceToolProvider = deviceToolProvider;
    this.screenshotToolProvider = screenshotToolProvider;
    this.appToolProvider = appToolProvider;
    this.fileToolProvider = fileToolProvider;
    this.shellToolProvider = shellToolProvider;
  }

  @Override
  public ToolRegistry get() {
    return provideToolRegistry(deviceToolProvider.get(), screenshotToolProvider.get(), appToolProvider.get(), fileToolProvider.get(), shellToolProvider.get());
  }

  public static AppModule_ProvideToolRegistryFactory create(Provider<DeviceTool> deviceToolProvider,
      Provider<ScreenshotTool> screenshotToolProvider, Provider<AppTool> appToolProvider,
      Provider<FileTool> fileToolProvider, Provider<ShellTool> shellToolProvider) {
    return new AppModule_ProvideToolRegistryFactory(deviceToolProvider, screenshotToolProvider, appToolProvider, fileToolProvider, shellToolProvider);
  }

  public static ToolRegistry provideToolRegistry(DeviceTool deviceTool,
      ScreenshotTool screenshotTool, AppTool appTool, FileTool fileTool, ShellTool shellTool) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideToolRegistry(deviceTool, screenshotTool, appTool, fileTool, shellTool));
  }
}
