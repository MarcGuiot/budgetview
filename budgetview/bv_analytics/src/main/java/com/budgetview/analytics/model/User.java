package com.budgetview.analytics.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class User {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField COHORT_WEEK;

  public static StringField EMAIL;

  public static DateField FIRST_DATE;
  public static DateField LAST_DATE;

  public static IntegerField JAR_VERSION;

  public static BooleanField PREVIOUS_USER;

  public static IntegerField PING_COUNT;

  public static DoubleField WEEKLY_USAGE;

  public static BooleanField ACTIVATED;
  public static BooleanField RETAINED;
  public static BooleanField PURCHASED;
  public static BooleanField LOST;

  public static DateField PURCHASE_DATE;
  public static IntegerField DAYS_BEFORE_PURCHASE;
  public static IntegerField PING_COUNT_ON_PURCHASE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("user");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    COHORT_WEEK = builder.declareIntegerField("cohortWeek");
    EMAIL = builder.declareStringField("email");
    FIRST_DATE = builder.declareDateField("firstDate");
    LAST_DATE = builder.declareDateField("lastDate");
    JAR_VERSION = builder.declareIntegerField("jarVersion");
    PREVIOUS_USER = builder.declareBooleanField("previousUser");
    PING_COUNT = builder.declareIntegerField("pingCount");
    WEEKLY_USAGE = builder.declareDoubleField("weeklyUsage");
    ACTIVATED = builder.declareBooleanField("activated");
    RETAINED = builder.declareBooleanField("retained");
    PURCHASED = builder.declareBooleanField("purchased");
    LOST = builder.declareBooleanField("lost");
    PURCHASE_DATE = builder.declareDateField("purchaseDate");
    DAYS_BEFORE_PURCHASE = builder.declareIntegerField("daysBeforePurchase");
    PING_COUNT_ON_PURCHASE = builder.declareIntegerField("pingCountOnPurchase");
    TYPE = builder.build();
  }
}
