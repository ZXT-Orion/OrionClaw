package com.orion.orionclaw.di;

import com.orion.orionclaw.accessibility.RefManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideRefManagerFactory implements Factory<RefManager> {
  @Override
  public RefManager get() {
    return provideRefManager();
  }

  public static AppModule_ProvideRefManagerFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static RefManager provideRefManager() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideRefManager());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideRefManagerFactory INSTANCE = new AppModule_ProvideRefManagerFactory();
  }
}
