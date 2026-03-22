package com.orion.orionclaw.agent;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class ContextManager_Factory implements Factory<ContextManager> {
  @Override
  public ContextManager get() {
    return newInstance();
  }

  public static ContextManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ContextManager newInstance() {
    return new ContextManager();
  }

  private static final class InstanceHolder {
    private static final ContextManager_Factory INSTANCE = new ContextManager_Factory();
  }
}
