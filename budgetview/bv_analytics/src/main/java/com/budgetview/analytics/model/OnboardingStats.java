package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class OnboardingStats {

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @Required
  public static DateField LAST_DAY;

  @DefaultInteger(0)
  public static IntegerField FIRST_TRY_COUNT;

  @DefaultInteger(0)
  public static IntegerField IMPORT_STARTED_ON_FIRST_TRY;

  @DefaultInteger(0)
  public static IntegerField CATEGORIZATION_STARTED_ON_FIRST_TRY;

  @DefaultInteger(0)
  public static IntegerField CATEGORIZATION_FINISHED_ON_FIRST_TRY;

  @DefaultInteger(0)
  public static IntegerField ONBOARDING_COMPLETED_ON_FIRST_TRY;

  public static DoubleField FIRST_TRY_COMPLETION_RATIO;
  public static DoubleField BOUNCE_BEFORE_IMPORT_RATIO;
  public static DoubleField COMPLETE_IMPORT_RATIO;
  public static DoubleField COMPLETE_CATEGORIZATION_RATIO;


  static {
    GlobTypeLoader.init(OnboardingStats.class);
  }
}
