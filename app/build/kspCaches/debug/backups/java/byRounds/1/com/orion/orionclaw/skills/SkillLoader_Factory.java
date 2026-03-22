package com.orion.orionclaw.skills;

import android.content.Context;
import com.orion.orionclaw.workspace.WorkspaceManager;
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
public final class SkillLoader_Factory implements Factory<SkillLoader> {
  private final Provider<Context> contextProvider;

  private final Provider<WorkspaceManager> workspaceManagerProvider;

  public SkillLoader_Factory(Provider<Context> contextProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    this.contextProvider = contextProvider;
    this.workspaceManagerProvider = workspaceManagerProvider;
  }

  @Override
  public SkillLoader get() {
    return newInstance(contextProvider.get(), workspaceManagerProvider.get());
  }

  public static SkillLoader_Factory create(Provider<Context> contextProvider,
      Provider<WorkspaceManager> workspaceManagerProvider) {
    return new SkillLoader_Factory(contextProvider, workspaceManagerProvider);
  }

  public static SkillLoader newInstance(Context context, WorkspaceManager workspaceManager) {
    return new SkillLoader(context, workspaceManager);
  }
}
