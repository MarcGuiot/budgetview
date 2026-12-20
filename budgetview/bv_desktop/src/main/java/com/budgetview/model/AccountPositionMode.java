package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class AccountPositionMode {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static BooleanField UPDATE_ACCOUNT_POSITION;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountPositionMode");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    UPDATE_ACCOUNT_POSITION = builder.declareBooleanField("updateAccountPosition");
    TYPE = builder.build();
  }
}
