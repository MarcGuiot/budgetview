package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class OnboardingStats {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static DateField LAST_DAY;

  public static IntegerField FIRST_TRY_COUNT;

  public static IntegerField IMPORT_STARTED_ON_FIRST_TRY;

  public static IntegerField CATEGORIZATION_STARTED_ON_FIRST_TRY;

  public static IntegerField CATEGORIZATION_FINISHED_ON_FIRST_TRY;

  public static IntegerField ONBOARDING_COMPLETED_ON_FIRST_TRY;

  public static DoubleField FIRST_TRY_COMPLETION_RATIO;
  public static DoubleField BOUNCE_BEFORE_IMPORT_RATIO;
  public static DoubleField COMPLETE_IMPORT_RATIO;
  public static DoubleField COMPLETE_CATEGORIZATION_RATIO;


  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("onboardingStats");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LAST_DAY = builder.declareDateField("lastDay", Required.UNIQUE_GLOB);
    FIRST_TRY_COUNT = builder.declareIntegerField("firstTryCount", DefaultInteger.create(0));
    IMPORT_STARTED_ON_FIRST_TRY = builder.declareIntegerField("importStartedOnFirstTry", DefaultInteger.create(0));
    CATEGORIZATION_STARTED_ON_FIRST_TRY = builder.declareIntegerField("categorizationStartedOnFirstTry", DefaultInteger.create(0));
    CATEGORIZATION_FINISHED_ON_FIRST_TRY = builder.declareIntegerField("categorizationFinishedOnFirstTry", DefaultInteger.create(0));
    ONBOARDING_COMPLETED_ON_FIRST_TRY = builder.declareIntegerField("onboardingCompletedOnFirstTry", DefaultInteger.create(0));
    FIRST_TRY_COMPLETION_RATIO = builder.declareDoubleField("firstTryCompletionRatio");
    BOUNCE_BEFORE_IMPORT_RATIO = builder.declareDoubleField("bounceBeforeImportRatio");
    COMPLETE_IMPORT_RATIO = builder.declareDoubleField("completeImportRatio");
    COMPLETE_CATEGORIZATION_RATIO = builder.declareDoubleField("completeCategorizationRatio");
    TYPE = builder.build();
  }
}
