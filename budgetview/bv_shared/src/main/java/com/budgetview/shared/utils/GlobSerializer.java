package com.budgetview.shared.utils;

import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;

public interface GlobSerializer {

  boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues);

  byte[] serializeData(FieldValues fieldValues);

  void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter);

  int getWriteVersion();
}
