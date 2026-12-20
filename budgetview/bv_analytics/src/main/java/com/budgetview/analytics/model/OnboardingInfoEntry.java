package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.utils.GlobTypeLoader;

public class OnboardingInfoEntry {
  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @Required
  public static DateField DATE;

  public static IntegerField COUNT;
  public static BooleanField INITIAL_STEPS_COMPLETED;
  public static BooleanField IMPORT_STARTED;
  public static BooleanField CATEGORIZATION_SELECTION_DONE;
  public static BooleanField CATEGORIZATION_AREA_SELECTION_DONE;
  public static BooleanField FIRST_CATEGORIZATION_DONE;
  public static BooleanField CATEGORIZATION_SKIPPED;
  public static BooleanField GOTO_BUDGET_SHOWN;

  static {
    GlobTypeLoader.init(OnboardingInfoEntry.class);
  }
}
