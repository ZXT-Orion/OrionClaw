package com.orion.orionclaw.di;

import com.orion.orionclaw.accessibility.RefManager;
import com.orion.orionclaw.accessibility.SnapshotBuilder;
import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.tools.DeviceTool;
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
public final class AppModule_ProvideDeviceToolFactory implements Factory<DeviceTool> {
  private final Provider<SnapshotBuilder> snapshotBuilderProvider;

  private final Provider<RefManager> refManagerProvider;

  private final Provider<CapabilityManager> capabilityManagerProvider;

  public AppModule_ProvideDeviceToolFactory(Provider<SnapshotBuilder> snapshotBuilderProvider,
      Provider<RefManager> refManagerProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    this.snapshotBuilderProvider = snapshotBuilderProvider;
    this.refManagerProvider = refManagerProvider;
    this.capabilityManagerProvider = capabilityManagerProvider;
  }

  @Override
  public DeviceTool get() {
    return provideDeviceTool(snapshotBuilderProvider.get(), refManagerProvider.get(), capabilityManagerProvider.get());
  }

  public static AppModule_ProvideDeviceToolFactory create(
      Provider<SnapshotBuilder> snapshotBuilderProvider, Provider<RefManager> refManagerProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    return new AppModule_ProvideDeviceToolFactory(snapshotBuilderProvider, refManagerProvider, capabilityManagerProvider);
  }

  public static DeviceTool provideDeviceTool(SnapshotBuilder snapshotBuilder, RefManager refManager,
      CapabilityManager capabilityManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDeviceTool(snapshotBuilder, refManager, capabilityManager));
  }
}
