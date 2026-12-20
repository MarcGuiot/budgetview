package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;

public class BankFormat {
  public static GlobType TYPE;

  public static IntegerField ID;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("bankFormat");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
  }
}
