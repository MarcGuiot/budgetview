package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class Experiment {
  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  public static IntegerField WEEK;

  public static StringField ACTION;

  static {
    GlobTypeLoader.init(Experiment.class);
  }
}
