package com.orion.orionclaw.ai;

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
public final class LLMProviderFactory_Factory implements Factory<LLMProviderFactory> {
  private final Provider<ProviderConfig> configProvider;

  public LLMProviderFactory_Factory(Provider<ProviderConfig> configProvider) {
    this.configProvider = configProvider;
  }

  @Override
  public LLMProviderFactory get() {
    return newInstance(configProvider.get());
  }

  public static LLMProviderFactory_Factory create(Provider<ProviderConfig> configProvider) {
    return new LLMProviderFactory_Factory(configProvider);
  }

  public static LLMProviderFactory newInstance(ProviderConfig config) {
    return new LLMProviderFactory(config);
  }
}
