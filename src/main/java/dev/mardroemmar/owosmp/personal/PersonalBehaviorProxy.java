package dev.mardroemmar.owosmp.personal;

import org.jetbrains.annotations.Nullable;

public interface PersonalBehaviorProxy {
  boolean owosmp$personalPvpEnabled();

  @Nullable
  Boolean owosmp$personalPvpEnabledRaw();

  void owosmp$setPersonalPvpEnabled(boolean enabled);

  boolean owosmp$personalKeepInventoryEnabled();

  @Nullable
  Boolean owosmp$personalKeepInventoryEnabledRaw();

  void owosmp$setPersonalKeepInventoryEnabled(boolean enabled);
}
