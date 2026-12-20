package com.budgetview.model;

import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.NoObfuscation;
import org.globsframework.core.metamodel.fields.IntegerField;

public class BankFormat {
  public static GlobType TYPE;

  @Key
  @NoObfuscation
  public static IntegerField ID;

  static {
    TypeLoader.init(BankFormat.class, "bankFormat");
  }
}
