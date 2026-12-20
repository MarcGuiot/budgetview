package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class Experiment {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField WEEK;

  public static StringField ACTION;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("experiment");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    WEEK = builder.declareIntegerField("week");
    ACTION = builder.declareStringField("action");
    TYPE = builder.build();
  }
}
