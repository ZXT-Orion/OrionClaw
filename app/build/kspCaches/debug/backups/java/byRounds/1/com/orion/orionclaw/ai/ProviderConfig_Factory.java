package com.orion.orionclaw.ai;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ProviderConfig_Factory implements Factory<ProviderConfig> {
  private final Provider<Context> contextProvider;

  public ProviderConfig_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ProviderConfig get() {
    return newInstance(contextProvider.get());
  }

  public static ProviderConfig_Factory create(Provider<Context> contextProvider) {
    return new ProviderConfig_Factory(contextProvider);
  }

  public static ProviderConfig newInstance(Context context) {
    return new ProviderConfig(context);
  }
}
