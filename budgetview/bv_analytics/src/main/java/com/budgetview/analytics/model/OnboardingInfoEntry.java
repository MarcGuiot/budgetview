package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class OnboardingInfoEntry {
  public static GlobType TYPE;

  public static IntegerField ID;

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
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("onboardingInfoEntry");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    DATE = builder.declareDateField("date", Required.UNIQUE_GLOB);
    COUNT = builder.declareIntegerField("count");
    INITIAL_STEPS_COMPLETED = builder.declareBooleanField("initialStepsCompleted");
    IMPORT_STARTED = builder.declareBooleanField("importStarted");
    CATEGORIZATION_SELECTION_DONE = builder.declareBooleanField("categorizationSelectionDone");
    CATEGORIZATION_AREA_SELECTION_DONE = builder.declareBooleanField("categorizationAreaSelectionDone");
    FIRST_CATEGORIZATION_DONE = builder.declareBooleanField("firstCategorizationDone");
    CATEGORIZATION_SKIPPED = builder.declareBooleanField("categorizationSkipped");
    GOTO_BUDGET_SHOWN = builder.declareBooleanField("gotoBudgetShown");
    TYPE = builder.build();
  }
}
