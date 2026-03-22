package com.orion.orionclaw.service;

import com.orion.orionclaw.agent.AgentLoop;
import com.orion.orionclaw.security.AppWhitelist;
import com.orion.orionclaw.security.PermissionGate;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class OrionClawService_MembersInjector implements MembersInjector<OrionClawService> {
  private final Provider<AgentLoop> agentLoopProvider;

  private final Provider<PermissionGate> permissionGateProvider;

  private final Provider<AppWhitelist> appWhitelistProvider;

  public OrionClawService_MembersInjector(Provider<AgentLoop> agentLoopProvider,
      Provider<PermissionGate> permissionGateProvider,
      Provider<AppWhitelist> appWhitelistProvider) {
    this.agentLoopProvider = agentLoopProvider;
    this.permissionGateProvider = permissionGateProvider;
    this.appWhitelistProvider = appWhitelistProvider;
  }

  public static MembersInjector<OrionClawService> create(Provider<AgentLoop> agentLoopProvider,
      Provider<PermissionGate> permissionGateProvider,
      Provider<AppWhitelist> appWhitelistProvider) {
    return new OrionClawService_MembersInjector(agentLoopProvider, permissionGateProvider, appWhitelistProvider);
  }

  @Override
  public void injectMembers(OrionClawService instance) {
    injectAgentLoop(instance, agentLoopProvider.get());
    injectPermissionGate(instance, permissionGateProvider.get());
    injectAppWhitelist(instance, appWhitelistProvider.get());
  }

  @InjectedFieldSignature("com.orion.orionclaw.service.OrionClawService.agentLoop")
  public static void injectAgentLoop(OrionClawService instance, AgentLoop agentLoop) {
    instance.agentLoop = agentLoop;
  }

  @InjectedFieldSignature("com.orion.orionclaw.service.OrionClawService.permissionGate")
  public static void injectPermissionGate(OrionClawService instance,
      PermissionGate permissionGate) {
    instance.permissionGate = permissionGate;
  }

  @InjectedFieldSignature("com.orion.orionclaw.service.OrionClawService.appWhitelist")
  public static void injectAppWhitelist(OrionClawService instance, AppWhitelist appWhitelist) {
    instance.appWhitelist = appWhitelist;
  }
}
