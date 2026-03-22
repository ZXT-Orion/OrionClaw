package com.orion.orionclaw.agent;

import com.orion.orionclaw.ai.LLMProviderFactory;
import com.orion.orionclaw.tools.ToolDispatcher;
import com.orion.orionclaw.tools.ToolRegistry;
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
public final class AgentLoop_Factory implements Factory<AgentLoop> {
  private final Provider<LLMProviderFactory> providerFactoryProvider;

  private final Provider<ToolRegistry> toolRegistryProvider;

  private final Provider<ToolDispatcher> toolDispatcherProvider;

  private final Provider<ContextManager> contextManagerProvider;

  private final Provider<SystemPromptBuilder> systemPromptBuilderProvider;

  public AgentLoop_Factory(Provider<LLMProviderFactory> providerFactoryProvider,
      Provider<ToolRegistry> toolRegistryProvider, Provider<ToolDispatcher> toolDispatcherProvider,
      Provider<ContextManager> contextManagerProvider,
      Provider<SystemPromptBuilder> systemPromptBuilderProvider) {
    this.providerFactoryProvider = providerFactoryProvider;
    this.toolRegistryProvider = toolRegistryProvider;
    this.toolDispatcherProvider = toolDispatcherProvider;
    this.contextManagerProvider = contextManagerProvider;
    this.systemPromptBuilderProvider = systemPromptBuilderProvider;
  }

  @Override
  public AgentLoop get() {
    return newInstance(providerFactoryProvider.get(), toolRegistryProvider.get(), toolDispatcherProvider.get(), contextManagerProvider.get(), systemPromptBuilderProvider.get());
  }

  public static AgentLoop_Factory create(Provider<LLMProviderFactory> providerFactoryProvider,
      Provider<ToolRegistry> toolRegistryProvider, Provider<ToolDispatcher> toolDispatcherProvider,
      Provider<ContextManager> contextManagerProvider,
      Provider<SystemPromptBuilder> systemPromptBuilderProvider) {
    return new AgentLoop_Factory(providerFactoryProvider, toolRegistryProvider, toolDispatcherProvider, contextManagerProvider, systemPromptBuilderProvider);
  }

  public static AgentLoop newInstance(LLMProviderFactory providerFactory, ToolRegistry toolRegistry,
      ToolDispatcher toolDispatcher, ContextManager contextManager,
      SystemPromptBuilder systemPromptBuilder) {
    return new AgentLoop(providerFactory, toolRegistry, toolDispatcher, contextManager, systemPromptBuilder);
  }
}
