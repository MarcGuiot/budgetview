package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class OnboardingCount {

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @Required
  public static DateField LAST_DAY;

  @DefaultInteger(0)
  public static IntegerField FIRST_TRY_COUNT;

  static {
    GlobTypeLoader.init(OnboardingCount.class);
  }

}
