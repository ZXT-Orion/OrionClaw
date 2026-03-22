package com.orion.orionclaw;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.orion.orionclaw.accessibility.RefManager;
import com.orion.orionclaw.accessibility.SnapshotBuilder;
import com.orion.orionclaw.agent.AgentLoop;
import com.orion.orionclaw.agent.ContextManager;
import com.orion.orionclaw.agent.SystemPromptBuilder;
import com.orion.orionclaw.ai.LLMProviderFactory;
import com.orion.orionclaw.ai.ProviderConfig;
import com.orion.orionclaw.data.ConversationDao;
import com.orion.orionclaw.data.MessageDao;
import com.orion.orionclaw.data.OrionDatabase;
import com.orion.orionclaw.di.AppModule_ProvideAppToolFactory;
import com.orion.orionclaw.di.AppModule_ProvideConversationDaoFactory;
import com.orion.orionclaw.di.AppModule_ProvideDatabaseFactory;
import com.orion.orionclaw.di.AppModule_ProvideDeviceToolFactory;
import com.orion.orionclaw.di.AppModule_ProvideFileToolFactory;
import com.orion.orionclaw.di.AppModule_ProvideMessageDaoFactory;
import com.orion.orionclaw.di.AppModule_ProvideRefManagerFactory;
import com.orion.orionclaw.di.AppModule_ProvideScreenshotToolFactory;
import com.orion.orionclaw.di.AppModule_ProvideShellToolFactory;
import com.orion.orionclaw.di.AppModule_ProvideSnapshotBuilderFactory;
import com.orion.orionclaw.di.AppModule_ProvideToolRegistryFactory;
import com.orion.orionclaw.security.AppWhitelist;
import com.orion.orionclaw.security.CapabilityManager;
import com.orion.orionclaw.security.PermissionGate;
import com.orion.orionclaw.service.OrionClawService;
import com.orion.orionclaw.service.OrionClawService_MembersInjector;
import com.orion.orionclaw.skills.SkillLoader;
import com.orion.orionclaw.tools.AppTool;
import com.orion.orionclaw.tools.DeviceTool;
import com.orion.orionclaw.tools.FileTool;
import com.orion.orionclaw.tools.ScreenshotTool;
import com.orion.orionclaw.tools.ShellTool;
import com.orion.orionclaw.tools.ToolDispatcher;
import com.orion.orionclaw.tools.ToolRegistry;
import com.orion.orionclaw.ui.chat.ChatViewModel;
import com.orion.orionclaw.ui.chat.ChatViewModel_HiltModules;
import com.orion.orionclaw.ui.settings.SettingsViewModel;
import com.orion.orionclaw.ui.settings.SettingsViewModel_HiltModules;
import com.orion.orionclaw.ui.setup.SetupViewModel;
import com.orion.orionclaw.ui.setup.SetupViewModel_HiltModules;
import com.orion.orionclaw.workspace.WorkspaceManager;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerOrionClawApp_HiltComponents_SingletonC {
  private DaggerOrionClawApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public OrionClawApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements OrionClawApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements OrionClawApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements OrionClawApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements OrionClawApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements OrionClawApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements OrionClawApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements OrionClawApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public OrionClawApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends OrionClawApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends OrionClawApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends OrionClawApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends OrionClawApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(3).put(LazyClassKeyProvider.com_orion_orionclaw_ui_chat_ChatViewModel, ChatViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_orion_orionclaw_ui_settings_SettingsViewModel, SettingsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_orion_orionclaw_ui_setup_SetupViewModel, SetupViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_orion_orionclaw_ui_settings_SettingsViewModel = "com.orion.orionclaw.ui.settings.SettingsViewModel";

      static String com_orion_orionclaw_ui_chat_ChatViewModel = "com.orion.orionclaw.ui.chat.ChatViewModel";

      static String com_orion_orionclaw_ui_setup_SetupViewModel = "com.orion.orionclaw.ui.setup.SetupViewModel";

      @KeepFieldType
      SettingsViewModel com_orion_orionclaw_ui_settings_SettingsViewModel2;

      @KeepFieldType
      ChatViewModel com_orion_orionclaw_ui_chat_ChatViewModel2;

      @KeepFieldType
      SetupViewModel com_orion_orionclaw_ui_setup_SetupViewModel2;
    }
  }

  private static final class ViewModelCImpl extends OrionClawApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<ChatViewModel> chatViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private Provider<SetupViewModel> setupViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.chatViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.setupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(3).put(LazyClassKeyProvider.com_orion_orionclaw_ui_chat_ChatViewModel, ((Provider) chatViewModelProvider)).put(LazyClassKeyProvider.com_orion_orionclaw_ui_settings_SettingsViewModel, ((Provider) settingsViewModelProvider)).put(LazyClassKeyProvider.com_orion_orionclaw_ui_setup_SetupViewModel, ((Provider) setupViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_orion_orionclaw_ui_setup_SetupViewModel = "com.orion.orionclaw.ui.setup.SetupViewModel";

      static String com_orion_orionclaw_ui_chat_ChatViewModel = "com.orion.orionclaw.ui.chat.ChatViewModel";

      static String com_orion_orionclaw_ui_settings_SettingsViewModel = "com.orion.orionclaw.ui.settings.SettingsViewModel";

      @KeepFieldType
      SetupViewModel com_orion_orionclaw_ui_setup_SetupViewModel2;

      @KeepFieldType
      ChatViewModel com_orion_orionclaw_ui_chat_ChatViewModel2;

      @KeepFieldType
      SettingsViewModel com_orion_orionclaw_ui_settings_SettingsViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.orion.orionclaw.ui.chat.ChatViewModel 
          return (T) new ChatViewModel(singletonCImpl.agentLoopProvider.get(), singletonCImpl.conversationDao(), singletonCImpl.messageDao());

          case 1: // com.orion.orionclaw.ui.settings.SettingsViewModel 
          return (T) new SettingsViewModel(singletonCImpl.permissionGateProvider.get(), singletonCImpl.appWhitelistProvider.get(), singletonCImpl.capabilityManagerProvider.get());

          case 2: // com.orion.orionclaw.ui.setup.SetupViewModel 
          return (T) new SetupViewModel(singletonCImpl.providerConfigProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends OrionClawApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends OrionClawApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectOrionClawService(OrionClawService orionClawService) {
      injectOrionClawService2(orionClawService);
    }

    private OrionClawService injectOrionClawService2(OrionClawService instance) {
      OrionClawService_MembersInjector.injectAgentLoop(instance, singletonCImpl.agentLoopProvider.get());
      OrionClawService_MembersInjector.injectPermissionGate(instance, singletonCImpl.permissionGateProvider.get());
      OrionClawService_MembersInjector.injectAppWhitelist(instance, singletonCImpl.appWhitelistProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends OrionClawApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<WorkspaceManager> workspaceManagerProvider;

    private Provider<ProviderConfig> providerConfigProvider;

    private Provider<LLMProviderFactory> lLMProviderFactoryProvider;

    private Provider<SnapshotBuilder> provideSnapshotBuilderProvider;

    private Provider<RefManager> provideRefManagerProvider;

    private Provider<CapabilityManager> capabilityManagerProvider;

    private Provider<DeviceTool> provideDeviceToolProvider;

    private Provider<ScreenshotTool> provideScreenshotToolProvider;

    private Provider<AppTool> provideAppToolProvider;

    private Provider<FileTool> provideFileToolProvider;

    private Provider<ShellTool> provideShellToolProvider;

    private Provider<ToolRegistry> provideToolRegistryProvider;

    private Provider<PermissionGate> permissionGateProvider;

    private Provider<ToolDispatcher> toolDispatcherProvider;

    private Provider<ContextManager> contextManagerProvider;

    private Provider<SkillLoader> skillLoaderProvider;

    private Provider<SystemPromptBuilder> systemPromptBuilderProvider;

    private Provider<AgentLoop> agentLoopProvider;

    private Provider<OrionDatabase> provideDatabaseProvider;

    private Provider<AppWhitelist> appWhitelistProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private ConversationDao conversationDao() {
      return AppModule_ProvideConversationDaoFactory.provideConversationDao(provideDatabaseProvider.get());
    }

    private MessageDao messageDao() {
      return AppModule_ProvideMessageDaoFactory.provideMessageDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.workspaceManagerProvider = DoubleCheck.provider(new SwitchingProvider<WorkspaceManager>(singletonCImpl, 0));
      this.providerConfigProvider = DoubleCheck.provider(new SwitchingProvider<ProviderConfig>(singletonCImpl, 3));
      this.lLMProviderFactoryProvider = DoubleCheck.provider(new SwitchingProvider<LLMProviderFactory>(singletonCImpl, 2));
      this.provideSnapshotBuilderProvider = DoubleCheck.provider(new SwitchingProvider<SnapshotBuilder>(singletonCImpl, 6));
      this.provideRefManagerProvider = DoubleCheck.provider(new SwitchingProvider<RefManager>(singletonCImpl, 7));
      this.capabilityManagerProvider = DoubleCheck.provider(new SwitchingProvider<CapabilityManager>(singletonCImpl, 8));
      this.provideDeviceToolProvider = DoubleCheck.provider(new SwitchingProvider<DeviceTool>(singletonCImpl, 5));
      this.provideScreenshotToolProvider = DoubleCheck.provider(new SwitchingProvider<ScreenshotTool>(singletonCImpl, 9));
      this.provideAppToolProvider = DoubleCheck.provider(new SwitchingProvider<AppTool>(singletonCImpl, 10));
      this.provideFileToolProvider = DoubleCheck.provider(new SwitchingProvider<FileTool>(singletonCImpl, 11));
      this.provideShellToolProvider = DoubleCheck.provider(new SwitchingProvider<ShellTool>(singletonCImpl, 12));
      this.provideToolRegistryProvider = DoubleCheck.provider(new SwitchingProvider<ToolRegistry>(singletonCImpl, 4));
      this.permissionGateProvider = DoubleCheck.provider(new SwitchingProvider<PermissionGate>(singletonCImpl, 14));
      this.toolDispatcherProvider = DoubleCheck.provider(new SwitchingProvider<ToolDispatcher>(singletonCImpl, 13));
      this.contextManagerProvider = DoubleCheck.provider(new SwitchingProvider<ContextManager>(singletonCImpl, 15));
      this.skillLoaderProvider = DoubleCheck.provider(new SwitchingProvider<SkillLoader>(singletonCImpl, 17));
      this.systemPromptBuilderProvider = DoubleCheck.provider(new SwitchingProvider<SystemPromptBuilder>(singletonCImpl, 16));
      this.agentLoopProvider = DoubleCheck.provider(new SwitchingProvider<AgentLoop>(singletonCImpl, 1));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<OrionDatabase>(singletonCImpl, 18));
      this.appWhitelistProvider = DoubleCheck.provider(new SwitchingProvider<AppWhitelist>(singletonCImpl, 19));
    }

    @Override
    public void injectOrionClawApp(OrionClawApp orionClawApp) {
      injectOrionClawApp2(orionClawApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private OrionClawApp injectOrionClawApp2(OrionClawApp instance) {
      OrionClawApp_MembersInjector.injectWorkspaceManager(instance, workspaceManagerProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.orion.orionclaw.workspace.WorkspaceManager 
          return (T) new WorkspaceManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.orion.orionclaw.agent.AgentLoop 
          return (T) new AgentLoop(singletonCImpl.lLMProviderFactoryProvider.get(), singletonCImpl.provideToolRegistryProvider.get(), singletonCImpl.toolDispatcherProvider.get(), singletonCImpl.contextManagerProvider.get(), singletonCImpl.systemPromptBuilderProvider.get());

          case 2: // com.orion.orionclaw.ai.LLMProviderFactory 
          return (T) new LLMProviderFactory(singletonCImpl.providerConfigProvider.get());

          case 3: // com.orion.orionclaw.ai.ProviderConfig 
          return (T) new ProviderConfig(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.orion.orionclaw.tools.ToolRegistry 
          return (T) AppModule_ProvideToolRegistryFactory.provideToolRegistry(singletonCImpl.provideDeviceToolProvider.get(), singletonCImpl.provideScreenshotToolProvider.get(), singletonCImpl.provideAppToolProvider.get(), singletonCImpl.provideFileToolProvider.get(), singletonCImpl.provideShellToolProvider.get());

          case 5: // com.orion.orionclaw.tools.DeviceTool 
          return (T) AppModule_ProvideDeviceToolFactory.provideDeviceTool(singletonCImpl.provideSnapshotBuilderProvider.get(), singletonCImpl.provideRefManagerProvider.get(), singletonCImpl.capabilityManagerProvider.get());

          case 6: // com.orion.orionclaw.accessibility.SnapshotBuilder 
          return (T) AppModule_ProvideSnapshotBuilderFactory.provideSnapshotBuilder();

          case 7: // com.orion.orionclaw.accessibility.RefManager 
          return (T) AppModule_ProvideRefManagerFactory.provideRefManager();

          case 8: // com.orion.orionclaw.security.CapabilityManager 
          return (T) new CapabilityManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 9: // com.orion.orionclaw.tools.ScreenshotTool 
          return (T) AppModule_ProvideScreenshotToolFactory.provideScreenshotTool(singletonCImpl.capabilityManagerProvider.get(), singletonCImpl.workspaceManagerProvider.get());

          case 10: // com.orion.orionclaw.tools.AppTool 
          return (T) AppModule_ProvideAppToolFactory.provideAppTool(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.capabilityManagerProvider.get());

          case 11: // com.orion.orionclaw.tools.FileTool 
          return (T) AppModule_ProvideFileToolFactory.provideFileTool(singletonCImpl.workspaceManagerProvider.get());

          case 12: // com.orion.orionclaw.tools.ShellTool 
          return (T) AppModule_ProvideShellToolFactory.provideShellTool(singletonCImpl.workspaceManagerProvider.get());

          case 13: // com.orion.orionclaw.tools.ToolDispatcher 
          return (T) new ToolDispatcher(singletonCImpl.provideToolRegistryProvider.get(), singletonCImpl.permissionGateProvider.get());

          case 14: // com.orion.orionclaw.security.PermissionGate 
          return (T) new PermissionGate(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 15: // com.orion.orionclaw.agent.ContextManager 
          return (T) new ContextManager();

          case 16: // com.orion.orionclaw.agent.SystemPromptBuilder 
          return (T) new SystemPromptBuilder(singletonCImpl.provideToolRegistryProvider.get(), singletonCImpl.permissionGateProvider.get(), singletonCImpl.capabilityManagerProvider.get(), singletonCImpl.skillLoaderProvider.get(), singletonCImpl.workspaceManagerProvider.get());

          case 17: // com.orion.orionclaw.skills.SkillLoader 
          return (T) new SkillLoader(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.workspaceManagerProvider.get());

          case 18: // com.orion.orionclaw.data.OrionDatabase 
          return (T) AppModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 19: // com.orion.orionclaw.security.AppWhitelist 
          return (T) new AppWhitelist(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
