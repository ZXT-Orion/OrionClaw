package com.orion.orionclaw.workspace;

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
public final class WorkspaceManager_Factory implements Factory<WorkspaceManager> {
  private final Provider<Context> contextProvider;

  public WorkspaceManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public WorkspaceManager get() {
    return newInstance(contextProvider.get());
  }

  public static WorkspaceManager_Factory create(Provider<Context> contextProvider) {
    return new WorkspaceManager_Factory(contextProvider);
  }

  public static WorkspaceManager newInstance(Context context) {
    return new WorkspaceManager(context);
  }
}
