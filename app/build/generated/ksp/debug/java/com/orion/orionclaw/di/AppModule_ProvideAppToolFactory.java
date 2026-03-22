package com.orion.orionclaw.di;

import android.content.Context;
import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.tools.AppTool;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AppModule_ProvideAppToolFactory implements Factory<AppTool> {
  private final Provider<Context> contextProvider;

  private final Provider<CapabilityManager> capabilityManagerProvider;

  public AppModule_ProvideAppToolFactory(Provider<Context> contextProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    this.contextProvider = contextProvider;
    this.capabilityManagerProvider = capabilityManagerProvider;
  }

  @Override
  public AppTool get() {
    return provideAppTool(contextProvider.get(), capabilityManagerProvider.get());
  }

  public static AppModule_ProvideAppToolFactory create(Provider<Context> contextProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    return new AppModule_ProvideAppToolFactory(contextProvider, capabilityManagerProvider);
  }

  public static AppTool provideAppTool(Context context, CapabilityManager capabilityManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAppTool(context, capabilityManager));
  }
}
