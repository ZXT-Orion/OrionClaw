package com.orion.orionclaw.di;

import com.orion.orionclaw.accessibility.SnapshotBuilder;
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
public final class AppModule_ProvideSnapshotBuilderFactory implements Factory<SnapshotBuilder> {
  @Override
  public SnapshotBuilder get() {
    return provideSnapshotBuilder();
  }

  public static AppModule_ProvideSnapshotBuilderFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SnapshotBuilder provideSnapshotBuilder() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSnapshotBuilder());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideSnapshotBuilderFactory INSTANCE = new AppModule_ProvideSnapshotBuilderFactory();
  }
}
