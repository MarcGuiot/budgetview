package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class UserEvaluationEntry {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static DateField DATE;

  public static BooleanField SATISFIED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("userEvaluationEntry");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    DATE = builder.declareDateField("date", Required.UNIQUE_GLOB);
    SATISFIED = builder.declareBooleanField("satisfied");
    TYPE = builder.build();
  }
}
