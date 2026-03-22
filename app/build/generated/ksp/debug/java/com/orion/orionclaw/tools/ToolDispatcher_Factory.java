package com.orion.orionclaw.tools;

import com.orion.orionclaw.security.PermissionGate;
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
public final class ToolDispatcher_Factory implements Factory<ToolDispatcher> {
  private final Provider<ToolRegistry> registryProvider;

  private final Provider<PermissionGate> permissionGateProvider;

  public ToolDispatcher_Factory(Provider<ToolRegistry> registryProvider,
      Provider<PermissionGate> permissionGateProvider) {
    this.registryProvider = registryProvider;
    this.permissionGateProvider = permissionGateProvider;
  }

  @Override
  public ToolDispatcher get() {
    return newInstance(registryProvider.get(), permissionGateProvider.get());
  }

  public static ToolDispatcher_Factory create(Provider<ToolRegistry> registryProvider,
      Provider<PermissionGate> permissionGateProvider) {
    return new ToolDispatcher_Factory(registryProvider, permissionGateProvider);
  }

  public static ToolDispatcher newInstance(ToolRegistry registry, PermissionGate permissionGate) {
    return new ToolDispatcher(registry, permissionGate);
  }
}
