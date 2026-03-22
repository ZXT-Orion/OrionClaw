package com.orion.orionclaw.ui.settings;

import com.orion.orionclaw.security.AppWhitelist;
import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.security.PermissionGate;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<PermissionGate> permissionGateProvider;

  private final Provider<AppWhitelist> appWhitelistProvider;

  private final Provider<CapabilityManager> capabilityManagerProvider;

  public SettingsViewModel_Factory(Provider<PermissionGate> permissionGateProvider,
      Provider<AppWhitelist> appWhitelistProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    this.permissionGateProvider = permissionGateProvider;
    this.appWhitelistProvider = appWhitelistProvider;
    this.capabilityManagerProvider = capabilityManagerProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(permissionGateProvider.get(), appWhitelistProvider.get(), capabilityManagerProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<PermissionGate> permissionGateProvider,
      Provider<AppWhitelist> appWhitelistProvider,
      Provider<CapabilityManager> capabilityManagerProvider) {
    return new SettingsViewModel_Factory(permissionGateProvider, appWhitelistProvider, capabilityManagerProvider);
  }

  public static SettingsViewModel newInstance(PermissionGate permissionGate,
      AppWhitelist appWhitelist, CapabilityManager capabilityManager) {
    return new SettingsViewModel(permissionGate, appWhitelist, capabilityManager);
  }
}
