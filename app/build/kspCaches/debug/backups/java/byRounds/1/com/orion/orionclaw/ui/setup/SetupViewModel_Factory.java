package com.orion.orionclaw.ui.setup;

import com.orion.orionclaw.ai.ProviderConfig;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class SetupViewModel_Factory implements Factory<SetupViewModel> {
  private final Provider<ProviderConfig> providerConfigProvider;

  public SetupViewModel_Factory(Provider<ProviderConfig> providerConfigProvider) {
    this.providerConfigProvider = providerConfigProvider;
  }

  @Override
  public SetupViewModel get() {
    return newInstance(providerConfigProvider.get());
  }

  public static SetupViewModel_Factory create(Provider<ProviderConfig> providerConfigProvider) {
    return new SetupViewModel_Factory(providerConfigProvider);
  }

  public static SetupViewModel newInstance(ProviderConfig providerConfig) {
    return new SetupViewModel(providerConfig);
  }
}
