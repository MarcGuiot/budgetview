package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class OnboardingCount {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static DateField LAST_DAY;

  public static IntegerField FIRST_TRY_COUNT;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("onboardingCount");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LAST_DAY = builder.declareDateField("lastDay", Required.UNIQUE_GLOB);
    FIRST_TRY_COUNT = builder.declareIntegerField("firstTryCount", DefaultInteger.create(0));
    TYPE = builder.build();
  }

}
